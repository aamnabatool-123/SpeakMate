package com.example.speakmate.ui;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.example.speakmate.databinding.ActivityFullHistoryBinding;

/**
 * Screen displaying full completed lesson history.
 */
public class FullHistoryActivity extends AppCompatActivity {

    private ActivityFullHistoryBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityFullHistoryBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.btnBack.setOnClickListener(v -> finish());
    }
}

// Integrated for SpeakMate release v1.0
