package com.example.speakmate.ui.fragment;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.speakmate.databinding.FragmentDiscoverBinding;
import com.example.speakmate.repository.CourseDataRepository;
import com.example.speakmate.repository.StudySetDataRepository;
import com.example.speakmate.repository.TopicDataRepository;
import com.example.speakmate.ui.AiTutorActivity;
import com.example.speakmate.ui.CourseUnitsActivity;
import com.example.speakmate.ui.CoursesActivity;
import com.example.speakmate.ui.StudySetDetailActivity;
import com.example.speakmate.ui.StudySetsActivity;
import com.example.speakmate.ui.TopicChaptersActivity;
import com.example.speakmate.ui.TopicsActivity;
import com.example.speakmate.ui.adapter.CourseAdapter;
import com.example.speakmate.ui.adapter.StudySetForYouAdapter;
import com.example.speakmate.ui.adapter.TopicAdapter;
import com.example.speakmate.util.ProgressTracker;

/**
 * Discover Fragment synchronized with real ProgressTracker data.
 */
public class DiscoverFragment extends Fragment {

    private FragmentDiscoverBinding binding;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentDiscoverBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        setupClickListeners();
        setupStudySetsForYou();
        setupCoursesForYou();
        setupTopicsForYou();
        updateDiscoverStats();
    }

    @Override
    public void onResume() {
        super.onResume();
        updateDiscoverStats();
    }

    private void updateDiscoverStats() {
        if (binding == null || getContext() == null) return;
        int streak = ProgressTracker.getStreak(getContext());
        int gems = ProgressTracker.getGems(getContext());
        int points = ProgressTracker.getPoints(getContext());

        binding.tvDiscoverStreakVal.setText(String.valueOf(streak));
        binding.tvDiscoverGemsVal.setText(String.valueOf(gems));
        binding.tvDiscoverTrophyVal.setText(points > 0 ? String.valueOf(points) : "10000+");
    }

    private void setupClickListeners() {
        // 3 Navigation Cards
        binding.cardNavStudySets.setOnClickListener(v ->
                startActivity(new Intent(getContext(), StudySetsActivity.class)));

        binding.cardNavCourses.setOnClickListener(v ->
                startActivity(new Intent(getContext(), CoursesActivity.class)));

        binding.cardNavTopics.setOnClickListener(v ->
                startActivity(new Intent(getContext(), TopicsActivity.class)));

        // AI Tutor Section
        binding.cardAiTutorSection.setOnClickListener(v ->
                startActivity(new Intent(getContext(), AiTutorActivity.class)));

        binding.btnStartTalking.setOnClickListener(v ->
                startActivity(new Intent(getContext(), AiTutorActivity.class)));

        // See All > Buttons
        binding.btnSeeAllStudySets.setOnClickListener(v ->
                startActivity(new Intent(getContext(), StudySetsActivity.class)));

        binding.btnSeeAllCourses.setOnClickListener(v ->
                startActivity(new Intent(getContext(), CoursesActivity.class)));

        binding.btnSeeAllTopics.setOnClickListener(v ->
                startActivity(new Intent(getContext(), TopicsActivity.class)));
    }

    private void setupStudySetsForYou() {
        StudySetForYouAdapter adapter = new StudySetForYouAdapter(
                StudySetDataRepository.getInstance().getDiscoverStudySetsForYou(),
                set -> {
                    Intent intent = new Intent(getContext(), StudySetDetailActivity.class);
                    intent.putExtra("set_id", set.getId());
                    startActivity(intent);
                }
        );
        binding.rvStudySetsForYou.setLayoutManager(
                new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false));
        binding.rvStudySetsForYou.setAdapter(adapter);
    }

    private void setupCoursesForYou() {
        CourseAdapter adapter = new CourseAdapter(
                CourseDataRepository.getInstance().getDiscoverCoursesForYou(),
                item -> {
                    Intent intent = new Intent(getContext(), CourseUnitsActivity.class);
                    intent.putExtra("course_id", item.getId());
                    startActivity(intent);
                }
        );
        binding.rvCoursesForYou.setLayoutManager(
                new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false));
        binding.rvCoursesForYou.setAdapter(adapter);
    }

    private void setupTopicsForYou() {
        TopicAdapter adapter = new TopicAdapter(
                TopicDataRepository.getInstance().getDiscoverTopicsForYou(),
                cat -> {
                    Intent intent = new Intent(getContext(), TopicChaptersActivity.class);
                    intent.putExtra("category_id", cat.getId());
                    startActivity(intent);
                }
        );
        binding.rvTopicsForYou.setLayoutManager(
                new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false));
        binding.rvTopicsForYou.setAdapter(adapter);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}

// Updated for SpeakMate modular release
