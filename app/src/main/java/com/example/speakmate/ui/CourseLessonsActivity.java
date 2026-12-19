package com.example.speakmate.ui;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.speakmate.databinding.ActivityCourseLessonsBinding;
import com.example.speakmate.repository.CourseDataRepository;
import com.example.speakmate.ui.adapter.CourseLessonAdapter;

import java.util.List;

public class CourseLessonsActivity extends AppCompatActivity {

    private ActivityCourseLessonsBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityCourseLessonsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        String unitId = getIntent().getStringExtra("unit_id");
        if (unitId == null) unitId = "u_eiken_1";

        String unitTitle = getIntent().getStringExtra("unit_title");
        if (unitTitle == null) unitTitle = "Global cuisine";

        binding.tvUnitTitle.setText(unitTitle);
        binding.tvObjectiveText.setText(CourseDataRepository.getInstance().getUnitObjective(unitTitle));
        binding.btnBack.setOnClickListener(v -> finish());

        List<CourseDataRepository.CourseLesson> lessons = CourseDataRepository.getInstance().getLessonsForUnit(unitId);
        binding.tvLessonsHeader.setText("0 / " + lessons.size() + " Lessons completed");

        CourseLessonAdapter adapter = new CourseLessonAdapter(lessons, lesson -> {
            Intent intent = new Intent(CourseLessonsActivity.this, CourseLessonFlowActivity.class);
            intent.putExtra("lesson_id", lesson.getId());
            intent.putExtra("lesson_title", lesson.getTitle());
            startActivity(intent);
        });

        binding.rvLessons.setLayoutManager(new LinearLayoutManager(this));
        binding.rvLessons.setAdapter(adapter);
    }
}

// Integrated for SpeakMate release v1.0
