package com.example.speakmate.ui;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;

import com.example.speakmate.databinding.ActivityTopicsBinding;
import com.example.speakmate.repository.TopicDataRepository;
import com.example.speakmate.ui.adapter.TopicAdapter;

public class TopicsActivity extends AppCompatActivity {

    private ActivityTopicsBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityTopicsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.btnBack.setOnClickListener(v -> finish());

        TopicAdapter adapter = new TopicAdapter(
                TopicDataRepository.getInstance().getCategories(),
                category -> {
                    Intent intent = new Intent(TopicsActivity.this, TopicChaptersActivity.class);
                    intent.putExtra("category_id", category.getId());
                    startActivity(intent);
                }
        );

        binding.rvTopicsGrid.setLayoutManager(new GridLayoutManager(this, 2));
        binding.rvTopicsGrid.setAdapter(adapter);
    }
}

// Integrated for SpeakMate release v1.0
