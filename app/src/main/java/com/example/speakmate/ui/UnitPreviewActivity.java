package com.example.speakmate.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.speakmate.R;
import com.example.speakmate.databinding.ActivityUnitPreviewBinding;
import com.example.speakmate.util.TextToSpeechHelper;
import com.google.android.material.card.MaterialCardView;

/**
 * Full-Screen Activity for Unit 1: What's Your Job? Detail View
 * with 10 scrollable vocabulary cards (TTS audio only) and Grammar card.
 */
public class UnitPreviewActivity extends AppCompatActivity {

    private ActivityUnitPreviewBinding binding;
    private TextToSpeechHelper ttsHelper;

    private final String[] vocabList = new String[]{
            "teacher", "doctor", "nurse", "engineer", "chef",
            "driver", "lawyer", "manager", "shop assistant", "student"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityUnitPreviewBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ttsHelper = new TextToSpeechHelper(this);

        setupVocabCards();
        setupListeners();
    }

    private void setupVocabCards() {
        binding.containerVocabCards.removeAllViews();
        for (String vocab : vocabList) {
            MaterialCardView card = new MaterialCardView(this);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    dpToPx(130),
                    dpToPx(85)
            );
            params.setMargins(0, 0, dpToPx(12), 0);
            card.setLayoutParams(params);
            card.setCardBackgroundColor(getColor(R.color.bg_dark_card));
            card.setRadius(dpToPx(14));
            card.setStrokeWidth(dpToPx(1.5f));
            card.setStrokeColor(getColor(R.color.indigo_glow));
            card.setClickable(true);
            card.setFocusable(true);

            LinearLayout inner = new LinearLayout(this);
            inner.setOrientation(LinearLayout.VERTICAL);
            inner.setGravity(android.view.Gravity.CENTER);
            inner.setPadding(dpToPx(8), dpToPx(8), dpToPx(8), dpToPx(8));

            TextView tvIcon = new TextView(this);
            tvIcon.setText("🔊");
            tvIcon.setTextSize(16);
            inner.addView(tvIcon);

            TextView tvWord = new TextView(this);
            tvWord.setText(vocab);
            tvWord.setTextSize(14);
            tvWord.setTextColor(getColor(R.color.text_primary));
            tvWord.setTypeface(null, android.graphics.Typeface.BOLD);
            tvWord.setGravity(android.view.Gravity.CENTER);
            tvWord.setPadding(0, dpToPx(4), 0, 0);
            inner.addView(tvWord);

            card.addView(inner);

            // Tapping card ONLY plays its spoken audio via TTS, nothing else!
            card.setOnClickListener(v -> {
                if (ttsHelper != null) {
                    ttsHelper.speak(vocab);
                }
            });

            binding.containerVocabCards.addView(card);
        }
    }

    private void setupListeners() {
        binding.btnBack.setOnClickListener(v -> finish());

        binding.btnStartUnitNow.setOnClickListener(v -> {
            Intent intent = new Intent(this, LearnLessonActivity.class);
            intent.putExtra("lesson_index", 0); // Start Lesson 1
            startActivity(intent);
            finish();
        });
    }

    private int dpToPx(float dp) {
        return (int) (dp * getResources().getDisplayMetrics().density);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (ttsHelper != null) {
            ttsHelper.shutdown();
        }
    }
}
