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
import com.example.speakmate.databinding.FragmentProgressBinding;
import com.example.speakmate.model.UserProfile;
import com.example.speakmate.repository.AuthRepository;
import com.example.speakmate.repository.UserProfileRepository;
import com.example.speakmate.ui.LoginActivity;
import com.google.firebase.auth.FirebaseUser;

/**
 * Fragment displaying user profile summary, XP/Rank stats, Speech Analyzer history entry, and Sign Out.
 */
public class ProgressFragment extends Fragment {

    private FragmentProgressBinding binding;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentProgressBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        AuthRepository authRepository = new AuthRepository();
        FirebaseUser user = authRepository.getCurrentUser();

        if (user != null && user.getEmail() != null) {
            binding.tvUserEmailProgress.setText(user.getEmail());
        } else {
            binding.tvUserEmailProgress.setText("guest@speakmate.app");
        }

        if (getContext() != null) {
            UserProfileRepository profileRepository = new UserProfileRepository(getContext());
            UserProfile profile = profileRepository.getLocalUserProfile();
            if (profile != null && profile.getEnglishLevel() != null) {
                binding.tvProficiencyBadgeProgress.setText("LEVEL: " + profile.getEnglishLevel().toUpperCase());
            }
        }

        binding.btnViewHistory.setOnClickListener(v -> {
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).openPracticeEvaluationDialog();
            }
        });

        binding.cardSpeechAnalyzer.setOnClickListener(v -> {
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).openPracticeEvaluationDialog();
            }
        });

        binding.btnSignOutProgress.setOnClickListener(v -> {
            authRepository.signOut();
            if (getActivity() != null) {
                Intent intent = new Intent(getActivity(), LoginActivity.class);
                startActivity(intent);
                getActivity().finish();
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
