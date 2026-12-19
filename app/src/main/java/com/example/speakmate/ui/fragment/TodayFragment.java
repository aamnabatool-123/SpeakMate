package com.example.speakmate.ui.fragment;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.speakmate.MainActivity;
import com.example.speakmate.R;
import com.example.speakmate.databinding.FragmentTodayBinding;
import com.example.speakmate.model.UserProfile;
import com.example.speakmate.repository.UserProfileRepository;
import com.example.speakmate.ui.DictionaryActivity;
import com.example.speakmate.ui.GrammarMasteryActivity;
import com.example.speakmate.ui.SoundPracticeActivity;
import com.example.speakmate.ui.SpeechAnalyzerActivity;
import com.example.speakmate.ui.VoiceModulationActivity;
import com.example.speakmate.util.ProgressTracker;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Today Screen fragment featuring streak/gems/XP header, 7 day circles,
 * Today's Tasks, Your Journey card, and AI Tools, synchronized with real ProgressTracker data.
 */
public class TodayFragment extends Fragment {

    private FragmentTodayBinding binding;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentTodayBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        setupProfileData();
        setupListeners();
        updateTodayData();
    }

    @Override
    public void onResume() {
        super.onResume();
        updateTodayData();
    }

    private void setupProfileData() {
        if (getContext() != null) {
            UserProfileRepository repository = new UserProfileRepository(getContext());
            UserProfile profile = repository.getLocalUserProfile();
            if (profile != null) {
                if (profile.getEnglishLevel() != null) {
                    binding.tvCefrLevel.setText(profile.getEnglishLevel() + " Learner");
                }
                if (profile.getEmail() != null && !profile.getEmail().isEmpty()) {
                    String username = profile.getEmail().split("@")[0];
                    binding.tvUserWelcome.setText("Welcome back, " + username + "! Keep your speaking momentum going.");
                }
            }
        }
    }

    private void updateTodayData() {
        if (binding == null || getContext() == null) return;

        int streak = ProgressTracker.getStreak(getContext());
        int gems = ProgressTracker.getGems(getContext());
        int points = ProgressTracker.getPoints(getContext());
        int lessonsCompleted = ProgressTracker.getLessonsCompleted(getContext());

        binding.tvStreakVal.setText(streak + " Days");
        binding.tvGemsVal.setText(String.valueOf(gems));
        binding.tvXpVal.setText(points + " XP");

        binding.tvTaskLearnProgress.setText("Progress: " + Math.min(3, lessonsCompleted) + " / 3 lessons completed");

        updateWeeklyGoalCircles();
    }

    private void updateWeeklyGoalCircles() {
        if (binding == null || getContext() == null) return;

        Calendar cal = Calendar.getInstance();
        SimpleDateFormat keyFormat = new SimpleDateFormat("yyyyMMdd", Locale.getDefault());
        List<ProgressTracker.HistoryItem> history = ProgressTracker.getLessonHistory(getContext());
        Set<String> completedDates = new HashSet<>();
        if (history != null) {
            for (ProgressTracker.HistoryItem item : history) {
                completedDates.add(keyFormat.format(new Date(item.timestamp)));
            }
        }

        TextView[] circles = {
                binding.tvCircle0, binding.tvCircle1, binding.tvCircle2,
                binding.tvCircle3, binding.tvCircle4, binding.tvCircle5, binding.tvCircle6
        };

        Calendar c = (Calendar) cal.clone();
        c.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY);

        for (int i = 0; i < 7; i++) {
            Calendar dayCal = (Calendar) c.clone();
            dayCal.add(Calendar.DAY_OF_YEAR, i);
            String dayKey = keyFormat.format(dayCal.getTime());
            boolean isCompleted = completedDates.contains(dayKey);

            TextView circle = circles[i];
            if (circle != null) {
                if (isCompleted) {
                    circle.setBackgroundResource(R.drawable.bg_skill_circle_blue);
                    circle.setText("OK");
                    circle.setTextColor(getResources().getColor(android.R.color.white, null));
                } else {
                    circle.setBackgroundResource(R.drawable.bg_btn_secondary_slate);
                    circle.setText("");
                    circle.setTextColor(getResources().getColor(R.color.text_secondary, null));
                }
            }
        }
    }

    private void setupListeners() {
        // Task 1: Practice Sounds
        binding.btnTaskPracticeSounds.setOnClickListener(v -> launchSoundPractice());
        binding.cardTaskPracticeSounds.setOnClickListener(v -> launchSoundPractice());

        // Task 2: Finish 3 lessons on Learn
        binding.btnTaskGoToLearn.setOnClickListener(v -> launchLearnTab());
        binding.cardTaskFinishLessons.setOnClickListener(v -> launchLearnTab());

        // Task 3: Practice Grammar
        binding.btnTaskGrammar.setOnClickListener(v -> launchGrammarMastery());
        binding.cardTaskGrammar.setOnClickListener(v -> launchGrammarMastery());

        // AI Tool 1: Speech Analyzer
        binding.cardToolSpeechAnalyzer.setOnClickListener(v ->
                startActivity(new Intent(requireContext(), SpeechAnalyzerActivity.class)));

        // AI Tool 2: Voice Modulation
        binding.cardToolVoiceModulation.setOnClickListener(v ->
                startActivity(new Intent(requireContext(), VoiceModulationActivity.class)));

        // AI Tool 3: Dictionary
        binding.cardToolDictionary.setOnClickListener(v ->
                startActivity(new Intent(requireContext(), DictionaryActivity.class)));
    }

    private void launchSoundPractice() {
        startActivity(new Intent(requireContext(), SoundPracticeActivity.class));
    }

    private void launchLearnTab() {
        if (getActivity() instanceof MainActivity) {
            ((MainActivity) getActivity()).navigateToTab(R.id.nav_learn);
        }
    }

    private void launchGrammarMastery() {
        startActivity(new Intent(requireContext(), GrammarMasteryActivity.class));
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}

// Updated for SpeakMate modular release
