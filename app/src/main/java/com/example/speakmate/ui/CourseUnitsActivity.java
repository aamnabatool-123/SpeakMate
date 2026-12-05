package com.example.speakmate.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.speakmate.databinding.ActivityCourseUnitsBinding;
import com.example.speakmate.repository.CourseDataRepository;
import com.example.speakmate.ui.adapter.CourseUnitAdapter;

import java.util.List;

public class CourseUnitsActivity extends AppCompatActivity {

    private ActivityCourseUnitsBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityCourseUnitsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        String courseId = getIntent().getStringExtra("course_id");
        if (courseId == null) courseId = "c_eiken";

        CourseDataRepository.CourseItem course = CourseDataRepository.getInstance().getCourseById(courseId);
        if (course != null) {
            binding.tvCourseTitle.setText(course.getTitle());
        }

        binding.btnBack.setOnClickListener(v -> finish());
        binding.btnUpgradeNow.setOnClickListener(v ->
                Toast.makeText(this, "Upgrade to SpeakMate Premium!", Toast.LENGTH_SHORT).show());

        List<CourseDataRepository.CourseUnit> units = CourseDataRepository.getInstance().getUnitsForCourse(courseId);
        CourseUnitAdapter adapter = new CourseUnitAdapter(units, unit -> {
            Intent intent = new Intent(CourseUnitsActivity.this, CourseLessonsActivity.class);
            intent.putExtra("unit_id", unit.getId());
            intent.putExtra("unit_title", unit.getTitle());
            startActivity(intent);
        });

        binding.rvUnits.setLayoutManager(new LinearLayoutManager(this));
        binding.rvUnits.setAdapter(adapter);
    }
}
