package com.example.speakmate.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;

import com.example.speakmate.R;
import com.example.speakmate.databinding.ActivityStudySetsBinding;
import com.example.speakmate.model.StudySet;
import com.example.speakmate.repository.StudySetDataRepository;
import com.example.speakmate.ui.adapter.StudySetGridAdapter;

import java.util.ArrayList;
import java.util.List;

public class StudySetsActivity extends AppCompatActivity {

    private ActivityStudySetsBinding binding;
    private final List<StudySet> displayedSets = new ArrayList<>();
    private StudySetGridAdapter adapter;
    private String currentFilter = "MOST LIKED";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityStudySetsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.btnBack.setOnClickListener(v -> finish());
        binding.btnCreateNewSet.setOnClickListener(v -> startActivity(new Intent(this, CreateStudySetActivity.class)));

        setupPills();
        setupRecyclerView();

        // Check if intent passed a specific filter or set ID
        if (getIntent().hasExtra("filter")) {
            currentFilter = getIntent().getStringExtra("filter");
        }
        filterData(currentFilter);
    }

    @Override
    protected void onResume() {
        super.onResume();
        filterData(currentFilter);
    }

    private void setupPills() {
        binding.pillMostLiked.setOnClickListener(v -> filterData("MOST LIKED"));
        binding.pillMySets.setOnClickListener(v -> filterData("MY SETS"));
        binding.pillIelts.setOnClickListener(v -> filterData("IELTS"));
        binding.pillToeic.setOnClickListener(v -> filterData("TOEIC"));
        binding.pillTravel.setOnClickListener(v -> filterData("TRAVEL"));
        binding.pillFood.setOnClickListener(v -> filterData("FOOD"));
        binding.pillCulture.setOnClickListener(v -> filterData("CULTURE"));
        binding.pillMusic.setOnClickListener(v -> filterData("MUSIC AND MOVIES"));
        binding.pillWork.setOnClickListener(v -> filterData("WORK"));
        binding.pillOther.setOnClickListener(v -> filterData("OTHER"));
    }

    private void filterData(String filterKey) {
        currentFilter = filterKey;
        resetPillStyles();

        TextView targetPill = binding.pillMostLiked;
        if (filterKey.startsWith("MY SETS")) targetPill = binding.pillMySets;
        else if (filterKey.startsWith("IELTS")) targetPill = binding.pillIelts;
        else if (filterKey.startsWith("TOEIC")) targetPill = binding.pillToeic;
        else if (filterKey.startsWith("TRAVEL")) targetPill = binding.pillTravel;
        else if (filterKey.startsWith("FOOD")) targetPill = binding.pillFood;
        else if (filterKey.startsWith("CULTURE")) targetPill = binding.pillCulture;
        else if (filterKey.startsWith("MUSIC")) targetPill = binding.pillMusic;
        else if (filterKey.startsWith("WORK")) targetPill = binding.pillWork;
        else if (filterKey.startsWith("OTHER")) targetPill = binding.pillOther;

        targetPill.setBackgroundResource(R.drawable.bg_pill_selected_white);
        targetPill.setTextColor(getResources().getColor(R.color.white, null));

        displayedSets.clear();
        displayedSets.addAll(StudySetDataRepository.getInstance().getSetsForFilter(filterKey));

        if (filterKey.startsWith("MY SETS")) {
            binding.pillMySets.setText("MY SETS " + displayedSets.size());
            if (displayedSets.isEmpty()) {
                binding.layoutEmptyState.setVisibility(View.VISIBLE);
                binding.btnCreateNewSet.setVisibility(View.VISIBLE);
                binding.rvSetsGrid.setVisibility(View.GONE);
            } else {
                binding.layoutEmptyState.setVisibility(View.GONE);
                binding.btnCreateNewSet.setVisibility(View.VISIBLE);
                binding.rvSetsGrid.setVisibility(View.VISIBLE);
            }
        } else {
            binding.layoutEmptyState.setVisibility(View.GONE);
            binding.btnCreateNewSet.setVisibility(View.GONE);
            binding.rvSetsGrid.setVisibility(View.VISIBLE);
        }

        if (adapter != null) {
            adapter.notifyDataSetChanged();
        }
    }

    private void resetPillStyles() {
        TextView[] pills = new TextView[]{
                binding.pillMostLiked, binding.pillMySets, binding.pillIelts, binding.pillToeic,
                binding.pillTravel, binding.pillFood, binding.pillCulture, binding.pillMusic,
                binding.pillWork, binding.pillOther
        };
        for (TextView p : pills) {
            p.setBackgroundResource(R.drawable.bg_pill_unselected_dark);
            p.setTextColor(getResources().getColor(R.color.discover_grey_text, null));
        }
    }

    private void setupRecyclerView() {
        adapter = new StudySetGridAdapter(displayedSets, new StudySetGridAdapter.OnSetClickListener() {
            @Override
            public void onSetClick(StudySet set) {
                Intent intent = new Intent(StudySetsActivity.this, StudySetDetailActivity.class);
                intent.putExtra("set_id", set.getId());
                startActivity(intent);
            }

            @Override
            public void onBookmarkToggle(StudySet set) {
                boolean bookmarked = StudySetDataRepository.getInstance().toggleBookmark(set.getId());
                Toast.makeText(StudySetsActivity.this, bookmarked ? "Saved to MY SETS" : "Removed from MY SETS", Toast.LENGTH_SHORT).show();
                filterData(currentFilter);
            }
        });
        binding.rvSetsGrid.setLayoutManager(new GridLayoutManager(this, 2));
        binding.rvSetsGrid.setAdapter(adapter);
    }
}

// Integrated for SpeakMate release v1.0
