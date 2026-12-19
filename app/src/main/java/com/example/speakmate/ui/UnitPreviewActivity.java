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
 * Full-Screen Activity for Unit Detail View
 * with scrollable vocabulary cards (TTS audio only) and Grammar card.
 */
public class UnitPreviewActivity extends AppCompatActivity {

    private ActivityUnitPreviewBinding binding;
    private TextToSpeechHelper ttsHelper;
    private int unitIndex = 0;

    private final String[] unitTitles = new String[]{
            "What's Your Job?",
            "Travel & Airport",
            "Daily Routine & Hobbies",
            "Business & Meetings",
            "Food & Restaurant",
            "Health & Doctor",
            "Shopping & Fashion",
            "Technology & Apps",
            "Weather & Nature",
            "Advanced Debate"
    };

    private final String[][] unitVocabLists = new String[][]{
            { "teacher", "doctor", "nurse", "engineer", "chef", "driver", "lawyer", "manager", "shop assistant", "student" }, // Unit 1
            { "passport", "boarding pass", "gate", "luggage", "customs", "delay", "arrival", "departure", "security", "terminal" }, // Unit 2
            { "wakeup", "breakfast", "commute", "workout", "dinner", "relax", "weekend", "hobby", "reading", "jogging" }, // Unit 3
            { "agenda", "milestone", "deadline", "budget", "strategy", "proposal", "feedback", "client", "quarterly", "sync" }, // Unit 4
            { "reservation", "menu", "appetizer", "salmon", "dessert", "waiter", "check", "chef", "table", "wine" }, // Unit 5
            { "symptom", "fever", "doctor", "prescription", "pharmacy", "headache", "recovery", "appointment", "clinic", "medicine" }, // Unit 6
            { "discount", "receipt", "fitting room", "cashier", "size", "refund", "jacket", "shoes", "style", "exchange" }, // Unit 7
            { "software", "database", "cloud", "network", "browser", "update", "workflow", "developer", "server", "security" }, // Unit 8
            { "forecast", "sunshine", "umbrella", "temperature", "breeze", "humidity", "storm", "thunder", "autumn", "winter" }, // Unit 9
            { "thesis", "argument", "rhetoric", "perspective", "evidence", "consensus", "debate", "analysis", "theory", "conclusion" } // Unit 10
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityUnitPreviewBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ttsHelper = new TextToSpeechHelper(this);

        if (getIntent() != null) {
            if (getIntent().hasExtra("unit_index")) {
                unitIndex = getIntent().getIntExtra("unit_index", 0);
            }
            if (getIntent().hasExtra("unit_title")) {
                String title = getIntent().getStringExtra("unit_title");
                binding.tvUnitTitleMain.setText(title);
                binding.tvUnitBadge.setText("Unit " + (unitIndex + 1) + " • 5 Lessons");
            } else if (unitIndex >= 0 && unitIndex < unitTitles.length) {
                binding.tvUnitTitleMain.setText(unitTitles[unitIndex]);
                binding.tvUnitBadge.setText("Unit " + (unitIndex + 1) + " • 5 Lessons");
            }
        }

        setupVocabCards();
        setupListeners();
    }

    private void setupVocabCards() {
        binding.containerVocabCards.removeAllViews();
        String[] vocabList = (unitIndex >= 0 && unitIndex < unitVocabLists.length) ? unitVocabLists[unitIndex] : unitVocabLists[0];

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
            tvIcon.setText("LISTEN");
            tvIcon.setTextSize(11);
            tvIcon.setTextColor(getColor(R.color.cyan_glow));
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
            intent.putExtra("unit_index", unitIndex);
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

// Integrated for SpeakMate release v1.0
