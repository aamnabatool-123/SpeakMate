package com.example.speakmate.ui;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.example.speakmate.databinding.ActivityDetailedScoresBinding;

/**
 * Screen displaying detailed proficiency scores and breakdown.
 */
public class DetailedScoresActivity extends AppCompatActivity {

    private ActivityDetailedScoresBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityDetailedScoresBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.btnBack.setOnClickListener(v -> finish());
    }
}

// Integrated for SpeakMate release v1.0
