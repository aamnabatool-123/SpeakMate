package com.example.speakmate.ui;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.speakmate.databinding.ActivityCoursesBinding;
import com.example.speakmate.repository.CourseDataRepository;
import com.example.speakmate.ui.adapter.CourseSectionAdapter;

public class CoursesActivity extends AppCompatActivity {

    private ActivityCoursesBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityCoursesBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.btnBack.setOnClickListener(v -> finish());

        CourseSectionAdapter adapter = new CourseSectionAdapter(
                CourseDataRepository.getInstance().getSections(),
                item -> {
                    Intent intent = new Intent(CoursesActivity.this, CourseUnitsActivity.class);
                    intent.putExtra("course_id", item.getId());
                    startActivity(intent);
                }
        );

        binding.rvSections.setLayoutManager(new LinearLayoutManager(this));
        binding.rvSections.setAdapter(adapter);
    }
}

// Integrated for SpeakMate release v1.0
