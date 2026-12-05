package com.example.speakmate.ui.fragment;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.speakmate.databinding.FragmentProgressBinding;
import com.example.speakmate.model.UserSession;
import com.example.speakmate.ui.DetailedScoresActivity;
import com.example.speakmate.ui.FullHistoryActivity;
import com.example.speakmate.ui.LoginActivity;
import com.example.speakmate.ui.SettingsActivity;
import com.example.speakmate.ui.SpeechAnalyzerActivity;
import com.example.speakmate.ui.dialog.BadgeDetailDialog;
import com.example.speakmate.ui.dialog.EditProfileDialog;
import com.example.speakmate.util.ProgressTracker;

/**
 * Fragment displaying complete Progress screen with Profile, Achievements, and Leaderboard tabs,
 * stats row, speech analyzer, proficiency breakdown, activity stats, and lesson history.
 */
public class ProgressFragment extends Fragment {

    private FragmentProgressBinding binding;
    private UserSession userSession;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentProgressBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        userSession = new UserSession(requireContext());

        setupTabs();
        loadUserData();
        setupListeners();
    }

    @Override
    public void onResume() {
        super.onResume();
        if (userSession != null) {
            userSession.reload();
            loadUserData();
        }
    }

    private void setupTabs() {
        binding.tabProfile.setOnClickListener(v -> selectTab(0));
        binding.tabAchievements.setOnClickListener(v -> selectTab(1));
        binding.tabLeaderboard.setOnClickListener(v -> selectTab(2));
    }

    private void selectTab(int index) {
        // Reset tabs appearance
        binding.tabProfile.setBackgroundResource(com.example.speakmate.R.drawable.bg_pill_unselected);
        binding.tabProfile.setTextColor(getResources().getColor(com.example.speakmate.R.color.discover_grey_text));

        binding.tabAchievements.setBackgroundResource(com.example.speakmate.R.drawable.bg_pill_unselected);
        binding.tabAchievements.setTextColor(getResources().getColor(com.example.speakmate.R.color.discover_grey_text));

        binding.tabLeaderboard.setBackgroundResource(com.example.speakmate.R.drawable.bg_pill_unselected);
        binding.tabLeaderboard.setTextColor(getResources().getColor(com.example.speakmate.R.color.discover_grey_text));

        binding.containerProfile.setVisibility(View.GONE);
        binding.containerAchievements.setVisibility(View.GONE);
        binding.containerLeaderboard.setVisibility(View.GONE);

        if (index == 0) {
            binding.tabProfile.setBackgroundResource(com.example.speakmate.R.drawable.bg_pill_selected);
            binding.tabProfile.setTextColor(getResources().getColor(com.example.speakmate.R.color.white));
            binding.containerProfile.setVisibility(View.VISIBLE);
        } else if (index == 1) {
            binding.tabAchievements.setBackgroundResource(com.example.speakmate.R.drawable.bg_pill_selected);
            binding.tabAchievements.setTextColor(getResources().getColor(com.example.speakmate.R.color.white));
            binding.containerAchievements.setVisibility(View.VISIBLE);
        } else {
            binding.tabLeaderboard.setBackgroundResource(com.example.speakmate.R.drawable.bg_pill_selected);
            binding.tabLeaderboard.setTextColor(getResources().getColor(com.example.speakmate.R.color.white));
            binding.containerLeaderboard.setVisibility(View.VISIBLE);
        }
    }

    private void loadUserData() {
        if (userSession.isGuest()) {
            binding.tvUserName.setText("Guest User");
            binding.tvUserSubtitle.setText("CEFR " + userSession.getCefrLevel() + " • Self Rated");
            binding.btnProficiencyAction.setText("Sign up");
            binding.tvStickyUserName.setText("Guest User");
        } else {
            binding.tvUserName.setText(userSession.getUserName());
            binding.tvUserSubtitle.setText("CEFR " + userSession.getCefrLevel() + " • Tested");
            binding.btnProficiencyAction.setText("View Detailed Report ->");
            binding.tvStickyUserName.setText(userSession.getUserName());
        }

        int points = ProgressTracker.getPoints(requireContext());
        int gems = ProgressTracker.getGems(requireContext());
        int streak = ProgressTracker.getStreak(requireContext());
        int words = ProgressTracker.getWords(requireContext());
        int lessons = ProgressTracker.getLessonsCompleted(requireContext());
        String learningTime = ProgressTracker.getLearningTimeString(requireContext());
        String rank = ProgressTracker.getRank(requireContext());

        binding.tvPointsValue.setText(String.valueOf(points));
        binding.tvRankValue.setText(rank);
        binding.tvGemsValue.setText(String.valueOf(gems));
        binding.tvStreakValue.setText(String.valueOf(streak));
        binding.tvWordsValue.setText(String.valueOf(words));

        binding.tvLessonsCompletedValue.setText(String.valueOf(lessons));
        binding.tvLearningTimeValue.setText(learningTime);
        binding.tvLeaderboardUserRank.setText("#" + rank);
        binding.tvStickyUserPoints.setText(points + " Points");
    }

    private void setupListeners() {
        binding.btnSettings.setOnClickListener(v -> {
            startActivity(new Intent(requireContext(), SettingsActivity.class));
        });

        binding.btnEditProfile.setOnClickListener(v -> {
            EditProfileDialog dialog = new EditProfileDialog();
            dialog.setOnProfileUpdatedListener(() -> {
                userSession.reload();
                loadUserData();
            });
            dialog.show(getParentFragmentManager(), "EditProfileDialog");
        });

        binding.cardSpeechAnalyzer.setOnClickListener(v -> {
            startActivity(new Intent(requireContext(), SpeechAnalyzerActivity.class));
        });

        binding.btnProficiencyAction.setOnClickListener(v -> {
            if (userSession.isGuest()) {
                startActivity(new Intent(requireContext(), LoginActivity.class));
            } else {
                startActivity(new Intent(requireContext(), DetailedScoresActivity.class));
            }
        });

        binding.tvSeeAllHistory.setOnClickListener(v -> {
            startActivity(new Intent(requireContext(), FullHistoryActivity.class));
        });

        // Achievement badges click listeners
        binding.badgeFirstLesson.setOnClickListener(v -> {
            BadgeDetailDialog.newInstance("First Lesson", "Complete your first speaking or listening lesson", 100)
                    .show(getParentFragmentManager(), "BadgeDialog");
        });
        binding.badge7DayStreak.setOnClickListener(v -> {
            BadgeDetailDialog.newInstance("7 Day Streak", "Maintain a daily learning streak for 7 consecutive days", 15)
                    .show(getParentFragmentManager(), "BadgeDialog");
        });
        binding.badge100Points.setOnClickListener(v -> {
            BadgeDetailDialog.newInstance("100 Points", "Earn a total of 100 XP points across lessons", 26)
                    .show(getParentFragmentManager(), "BadgeDialog");
        });
        binding.badge50Words.setOnClickListener(v -> {
            BadgeDetailDialog.newInstance("50 Words", "Learn and practice 50 vocabulary words", 10)
                    .show(getParentFragmentManager(), "BadgeDialog");
        });
        binding.badgePronunciationPro.setOnClickListener(v -> {
            BadgeDetailDialog.newInstance("Pronunciation Pro", "Achieve 90%+ in Pronunciation across 5 speech evaluations", 40)
                    .show(getParentFragmentManager(), "BadgeDialog");
        });
        binding.badgePerfectScore.setOnClickListener(v -> {
            BadgeDetailDialog.newInstance("Perfect Score", "Get 100% score on any lesson evaluation", 0)
                    .show(getParentFragmentManager(), "BadgeDialog");
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
