package com.example.speakmate.ui;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.speakmate.databinding.ActivityTopicLessonsBinding;
import com.example.speakmate.repository.TopicDataRepository;
import com.example.speakmate.ui.adapter.TopicLessonAdapter;

import java.util.List;

public class TopicLessonsActivity extends AppCompatActivity {

    private ActivityTopicLessonsBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityTopicLessonsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        String chapterId = getIntent().getStringExtra("chapter_id");
        if (chapterId == null) chapterId = "ch_tt_challenge";

        String chapterTitle = getIntent().getStringExtra("chapter_title");
        if (chapterTitle == null) chapterTitle = "Tongue Twister Challenge!";

        binding.tvChapterTitle.setText(chapterTitle);
        binding.btnBack.setOnClickListener(v -> finish());

        List<TopicDataRepository.TopicLesson> lessons = TopicDataRepository.getInstance().getLessonsForChapter(chapterId);
        binding.tvLessonsCompletedText.setText("0 / " + lessons.size() + " Lessons completed");

        TopicLessonAdapter adapter = new TopicLessonAdapter(lessons, lesson -> {
            Intent intent = new Intent(TopicLessonsActivity.this, TopicLessonFlowActivity.class);
            intent.putExtra("lesson_id", lesson.getId());
            intent.putExtra("lesson_title", lesson.getTitle());
            startActivity(intent);
        });

        binding.rvLessons.setLayoutManager(new LinearLayoutManager(this));
        binding.rvLessons.setAdapter(adapter);
    }
}

// Integrated for SpeakMate release v1.0
