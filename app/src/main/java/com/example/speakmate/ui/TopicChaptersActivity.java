package com.example.speakmate.ui;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.speakmate.databinding.ActivityTopicChaptersBinding;
import com.example.speakmate.repository.TopicDataRepository;
import com.example.speakmate.ui.adapter.TopicChapterAdapter;

import java.util.List;

public class TopicChaptersActivity extends AppCompatActivity {

    private ActivityTopicChaptersBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityTopicChaptersBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        String categoryId = getIntent().getStringExtra("category_id");
        if (categoryId == null) categoryId = "top_new";

        TopicDataRepository.TopicCategory cat = TopicDataRepository.getInstance().getCategoryById(categoryId);
        if (cat != null) {
            binding.tvCategoryTitle.setText(cat.getTitle());
        }

        binding.btnBack.setOnClickListener(v -> finish());

        List<TopicDataRepository.TopicChapter> chapters = TopicDataRepository.getInstance().getChaptersForCategory(categoryId);
        TopicChapterAdapter adapter = new TopicChapterAdapter(chapters, chapter -> {
            Intent intent = new Intent(TopicChaptersActivity.this, TopicLessonsActivity.class);
            intent.putExtra("chapter_id", chapter.getId());
            intent.putExtra("chapter_title", chapter.getTitle());
            startActivity(intent);
        });

        binding.rvChapters.setLayoutManager(new LinearLayoutManager(this));
        binding.rvChapters.setAdapter(adapter);
    }
}

// Integrated for SpeakMate release v1.0
