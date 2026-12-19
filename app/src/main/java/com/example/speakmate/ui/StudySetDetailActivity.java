package com.example.speakmate.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.speakmate.R;
import com.example.speakmate.databinding.ActivityStudySetDetailBinding;
import com.example.speakmate.model.StudySet;
import com.example.speakmate.repository.StudySetDataRepository;
import com.example.speakmate.ui.adapter.StudySetDetailAdapter;
import com.example.speakmate.util.TextToSpeechHelper;

import java.util.List;

public class StudySetDetailActivity extends AppCompatActivity {

    private ActivityStudySetDetailBinding binding;
    private TextToSpeechHelper ttsHelper;
    private StudySet studySet;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityStudySetDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ttsHelper = new TextToSpeechHelper(this);

        String setId = getIntent().getStringExtra("set_id");
        if (setId == null) setId = "s_ml_1";

        studySet = StudySetDataRepository.getInstance().getSetById(setId);
        if (studySet == null) {
            studySet = StudySetDataRepository.getInstance().getDiscoverStudySetsForYou().get(0);
        }

        setupViews();
    }

    private void setupViews() {
        binding.btnClose.setOnClickListener(v -> finish());

        binding.tvTitle.setText(studySet.getTitle());
        binding.tvAuthor.setText("Created by " + studySet.getAuthor());
        binding.tvCategoryBadge.setText(studySet.getEmoji() + " " + studySet.getCategory());

        String likesText = studySet.getLikesCount() >= 1000 ? String.format("❤️ %.1fK Likes", studySet.getLikesCount() / 1000.0) : "❤️ " + studySet.getLikesCount() + " Likes";
        binding.btnLikesPill.setText(likesText);

        updateBookmarkIcon();
        binding.btnBookmark.setOnClickListener(v -> {
            boolean isBookmarked = StudySetDataRepository.getInstance().toggleBookmark(studySet.getId());
            updateBookmarkIcon();
            Toast.makeText(this, isBookmarked ? "Saved to MY SETS" : "Removed from MY SETS", Toast.LENGTH_SHORT).show();
        });

        binding.btnSharePill.setOnClickListener(v ->
                Toast.makeText(this, "Shared study set link!", Toast.LENGTH_SHORT).show());

        List<StudySetDataRepository.StudySetWord> words = StudySetDataRepository.getInstance().getWordsForSet(studySet.getId());
        StudySetDetailAdapter adapter = new StudySetDetailAdapter(words, word -> {
            if (ttsHelper != null) {
                ttsHelper.speak(word.getWord());
            }
        });

        binding.rvWords.setLayoutManager(new LinearLayoutManager(this));
        binding.rvWords.setAdapter(adapter);

        binding.btnPractice.setOnClickListener(v -> {
            Intent intent = new Intent(this, StudySetPracticeActivity.class);
            intent.putExtra("set_id", studySet.getId());
            startActivity(intent);
        });
    }

    private void updateBookmarkIcon() {
        boolean isBookmarked = StudySetDataRepository.getInstance().isBookmarked(studySet.getId());
        binding.btnBookmark.setImageResource(isBookmarked ? R.drawable.ic_bookmark_filled : R.drawable.ic_bookmark);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (ttsHelper != null) {
            ttsHelper.shutdown();
        }
    }
}

// Integrated for SpeakMate release v1.0
