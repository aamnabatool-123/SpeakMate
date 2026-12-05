package com.example.speakmate.ui.fragment;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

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
import com.example.speakmate.ui.ShadowingActivity;
import com.example.speakmate.ui.ShortVideosActivity;
import com.example.speakmate.ui.SoundPracticeActivity;
import com.example.speakmate.ui.SpeechAnalyzerActivity;
import com.example.speakmate.ui.VoiceModulationActivity;

/**
 * Today Screen fragment featuring streak/gems/XP header, 7 day circles,
 * Today's Tasks (Practice sounds, Finish 3 lessons on Learn, Practice grammar),
 * Your Journey card, and 5 AI Tools (Speech Analyzer, Voice Modulation, Short Videos, Shadowing, Dictionary).
 */
public class TodayFragment extends Fragment {

    private FragmentTodayBinding binding;
    private int completedLessonsCount = 1;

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
        updateTaskProgressText();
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

        // AI Tool 3: Short Videos (BETA)
        binding.cardToolShortVideos.setOnClickListener(v ->
                startActivity(new Intent(requireContext(), ShortVideosActivity.class)));

        // AI Tool 4: Shadowing (BETA)
        binding.cardToolShadowing.setOnClickListener(v ->
                startActivity(new Intent(requireContext(), ShadowingActivity.class)));

        // AI Tool 5: Dictionary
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

    public void incrementTaskProgress() {
        if (completedLessonsCount < 3) {
            completedLessonsCount++;
            updateTaskProgressText();
        }
    }

    private void updateTaskProgressText() {
        if (binding != null) {
            binding.tvTaskLearnProgress.setText("Progress: " + completedLessonsCount + " / 3 lessons completed");
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
