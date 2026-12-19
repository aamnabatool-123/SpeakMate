package com.example.speakmate.ui;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.example.speakmate.databinding.ActivityIeltsAnalysisBinding;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * Screen displaying IELTS test analysis results, equivalent exam scores, core skill breakdown,
 * dynamic coach insight, and transcript.
 */
public class IeltsAnalysisActivity extends AppCompatActivity {

    private ActivityIeltsAnalysisBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityIeltsAnalysisBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.btnBack.setOnClickListener(v -> finish());

        int overallScore = getIntent().getIntExtra("overall_score", 82);
        String transcript = getIntent().getStringExtra("transcript");
        if (transcript == null || transcript.isEmpty()) {
            transcript = "No transcript recorded.";
        }

        long now = System.currentTimeMillis();
        SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy-HH-mm", Locale.getDefault());
        String timestampTitle = "New Recording " + sdf.format(new Date(now));
        binding.tvAnalysisTitle.setText(timestampTitle);

        SimpleDateFormat dateSdf = new SimpleDateFormat("MMM d, yyyy", Locale.getDefault());
        binding.tvDateTimeDuration.setText(dateSdf.format(new Date(now)) + " • 180 seconds");

        // Calculate band / equivalent scores from overall score
        double ieltsBand = Math.min(9.0, Math.max(4.0, (overallScore / 10.0) + 1.0));
        binding.tvOverallScore.setText(String.format(Locale.getDefault(), "%.1f / 9.0", ieltsBand));
        binding.tvEqIelts.setText(String.format(Locale.getDefault(), "%.1f", ieltsBand));
        binding.tvEqToefl.setText(String.valueOf(70 + (int)(ieltsBand * 4)));
        binding.tvEqCefr.setText(ieltsBand >= 8.0 ? "C2" : (ieltsBand >= 7.0 ? "C1" : (ieltsBand >= 5.5 ? "B2" : "B1")));
        binding.tvEqPte.setText(String.valueOf(50 + (int)(ieltsBand * 3.5)));
        binding.tvEqToeic.setText(String.valueOf(120 + (int)(ieltsBand * 7)));

        int pron = Math.min(98, overallScore + 3);
        int inton = Math.min(95, overallScore);
        int fluen = Math.min(96, overallScore - 2);

        binding.tvScorePronunciation.setText(pron + "%");
        binding.tvScoreIntonation.setText(inton + "%");
        binding.tvScoreFluency.setText(fluen + "%");
        binding.tvScoreGrammar.setText("--");
        binding.tvScoreVocabulary.setText("--");

        binding.tvFullTranscript.setText(transcript);
        binding.tvCoachInsight.setText("Your pronunciation is strong (" + pron + "%). Focus on expanding complex grammatical structures and reducing hesitation.");
    }
}

// Integrated for SpeakMate release v1.0
